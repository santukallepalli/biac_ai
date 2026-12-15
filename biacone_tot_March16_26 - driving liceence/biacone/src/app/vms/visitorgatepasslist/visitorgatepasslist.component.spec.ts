import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VisitorgatepasslistComponent } from './visitorgatepasslist.component';

describe('VisitorgatepasslistComponent', () => {
  let component: VisitorgatepasslistComponent;
  let fixture: ComponentFixture<VisitorgatepasslistComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VisitorgatepasslistComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VisitorgatepasslistComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
