import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { AllvisitorFormComponent } from './allvisitor-form.component';

describe('AllvisitorFormComponent', () => {
  let component: AllvisitorFormComponent;
  let fixture: ComponentFixture<AllvisitorFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ AllvisitorFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AllvisitorFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
