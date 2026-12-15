import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { AllvisitorListComponent } from './allvisitor-list.component';

describe('AllvisitorListComponent', () => {
  let component: AllvisitorListComponent;
  let fixture: ComponentFixture<AllvisitorListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ AllvisitorListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AllvisitorListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
