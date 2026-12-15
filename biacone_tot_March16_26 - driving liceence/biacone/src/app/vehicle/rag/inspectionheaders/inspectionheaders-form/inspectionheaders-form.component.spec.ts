import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { InspectionheadersFormComponent } from './inspectionheaders-form.component';

describe('InspectionheadersFormComponent', () => {
  let component: InspectionheadersFormComponent;
  let fixture: ComponentFixture<InspectionheadersFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ InspectionheadersFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InspectionheadersFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
